import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import App from "./App";

const sessionResponse = {
  success: true,
  data: { userId: "admin", roles: ["R09"], dataScope: "ALL" },
};

const schoolInfoResponse = {
  success: true,
  data: {
    items: [
      {
        education_office_name: "서울특별시교육청",
        school_name: "가락고등학교",
        school_kind: "고등학교",
        location_name: "서울특별시",
        foundation_type: "공립",
        road_address: "서울특별시 송파구 송이로 42",
        telephone_number: "02-0000-0000",
      },
      {
        education_office_name: "서울특별시교육청",
        school_name: "가락중학교",
        school_kind: "중학교",
        location_name: "서울특별시",
        foundation_type: "공립",
        road_address: "서울특별시 송파구 송이로 45",
        telephone_number: "02-1111-1111",
      },
    ],
    renderedCount: 2,
    screenId: "SCR-SCHOOL-INFO",
    requiredRole: "R09",
  },
};

function jsonResponse(body: unknown, status = 200) {
  return Promise.resolve(
    new Response(JSON.stringify(body), {
      status,
      headers: { "Content-Type": "application/json" },
    }),
  );
}

beforeEach(() => {
  window.history.pushState({}, "", "/admin/integrations/school-info");
  window.localStorage.clear();
});

afterEach(() => {
  vi.unstubAllGlobals();
  vi.restoreAllMocks();
});

test("학교정보 조회 메뉴 경로와 검색 조건 없는 조회 결과 표를 렌더링한다", async () => {
  const fetchMock = vi
    .fn()
    .mockImplementationOnce(() => jsonResponse(sessionResponse))
    .mockImplementationOnce(() => jsonResponse(schoolInfoResponse));
  vi.stubGlobal("fetch", fetchMock);

  render(<App />);

  expect(
    await screen.findByRole("heading", { name: "학교정보 조회" }),
  ).toBeInTheDocument();
  expect(
    screen.getByText("시스템 관리 > 외부 연동 > 학교 정보 조회"),
  ).toBeInTheDocument();
  expect(screen.getByRole("link", { name: "학교정보 조회" })).toBeVisible();
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "조회" })).not.toBeDisabled(),
  );

  await userEvent.click(screen.getByRole("button", { name: "조회" }));

  await waitFor(() =>
    expect(fetchMock).toHaveBeenCalledWith(
      "/api/admin/school-info?page=1&size=100",
      expect.objectContaining({ credentials: "include" }),
    ),
  );
  expect((await screen.findAllByText("실제 표시 2건")).length).toBeGreaterThan(
    0,
  );
  expect(
    screen.getByRole("columnheader", { name: "교육청명" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("columnheader", { name: "학교명" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("columnheader", { name: "학교종류" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("columnheader", { name: "소재지" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("columnheader", { name: "설립구분" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("columnheader", { name: "도로명주소" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("columnheader", { name: "전화번호" }),
  ).toBeInTheDocument();
  expect(screen.getByText("가락고등학교")).toBeInTheDocument();
});

test("학교명과 시도교육청 조건으로 조회하고 실제 렌더링 행 수를 기준으로 표기한다", async () => {
  const user = userEvent.setup();
  const fetchMock = vi
    .fn()
    .mockImplementationOnce(() => jsonResponse(sessionResponse))
    .mockImplementationOnce(() => jsonResponse(schoolInfoResponse));
  vi.stubGlobal("fetch", fetchMock);

  render(<App />);

  await screen.findByRole("heading", { name: "학교정보 조회" });
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "조회" })).not.toBeDisabled(),
  );
  await user.type(screen.getByLabelText("학교명"), "가락");
  await user.type(screen.getByLabelText("시도교육청"), "B10");
  await user.click(screen.getByRole("button", { name: "조회" }));

  await waitFor(() =>
    expect(fetchMock).toHaveBeenCalledWith(
      "/api/admin/school-info?schoolName=%EA%B0%80%EB%9D%BD&educationOfficeCode=B10&page=1&size=100",
      expect.objectContaining({ credentials: "include" }),
    ),
  );
  expect((await screen.findAllByText("실제 표시 2건")).length).toBeGreaterThan(
    0,
  );
});

test("INFO-200 빈 결과는 오류 배너 없이 결과 없음 안내를 표시한다", async () => {
  const fetchMock = vi
    .fn()
    .mockImplementationOnce(() => jsonResponse(sessionResponse))
    .mockImplementationOnce(() =>
      jsonResponse({
        success: true,
        data: {
          items: [],
          renderedCount: 0,
          screenId: "SCR-SCHOOL-INFO",
          requiredRole: "R09",
        },
      }),
    );
  vi.stubGlobal("fetch", fetchMock);

  render(<App />);

  await screen.findByRole("heading", { name: "학교정보 조회" });
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "조회" })).not.toBeDisabled(),
  );
  await userEvent.click(screen.getByRole("button", { name: "조회" }));

  expect(
    (await screen.findAllByText("조회 결과가 없습니다")).length,
  ).toBeGreaterThan(0);
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
});

test("외부 오류는 민감정보 없는 요약 사유만 오류 영역에 표시한다", async () => {
  const fetchMock = vi
    .fn()
    .mockImplementationOnce(() => jsonResponse(sessionResponse))
    .mockImplementationOnce(() =>
      jsonResponse(
        {
          success: false,
          error: {
            code: "NEIS_ERROR",
            message: "NEIS 연동 실패: 일시적으로 조회할 수 없습니다.",
          },
        },
        400,
      ),
    );
  vi.stubGlobal("fetch", fetchMock);

  render(<App />);

  await screen.findByRole("heading", { name: "학교정보 조회" });
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "조회" })).not.toBeDisabled(),
  );
  await userEvent.click(screen.getByRole("button", { name: "조회" }));

  const alert = await screen.findByRole("alert");
  expect(alert).toHaveTextContent(
    "NEIS 연동 실패: 일시적으로 조회할 수 없습니다.",
  );
  expect(alert).not.toHaveTextContent("NEIS_OPEN_API_KEY");
  expect(alert).not.toHaveTextContent("java.");
});
